import {BrowserRouter,Route,Routes} from "react-router-dom"
import {NotFound} from "./pages/NotFound/NotFound.tsx"
import {Register} from "./pages/Register"
import {Login} from "./pages/Login"
import {Home} from "./pages/Home"
import {ForgotPassword} from "./pages/ForgotPassword"
import {ProfilePage} from "./pages/ProfilePage"
import {SetPassword} from "./pages/SetPassword"
import {UserSettings} from "./pages/UserSettings"
import {BandWikiPage} from "./pages/BandWikiPage"
import {ArtistWikiPage} from "./pages/ArtistWikiPage"
import {AlbumWikiPage} from "./pages/AlbumWikiPage"
import {EventWikiPage} from "./pages/EventWikiPage"
import {SearchResultsPage} from "./pages/SearchResultsPage"
import {AddAlbum} from "./pages/AddAlbum"
import {AddArtist} from "./pages/AddArtist"
import {AddEvent} from "./pages/AddEvent"
import {AddBand} from "./pages/AddBand"
import {AddBandMembers} from "./pages/AddBandMembers"
import {EditAlbum} from "./pages/EditAlbum";

const routes=[
    {path:'/',element:<Home/>},
    {path:'/register',element:<Register/>},
    {path:'/login',element:<Login/>},
    {path:'/forgot-password',element:<ForgotPassword/>},
    {path:'/reset-password',element:<SetPassword/>},
    {path:'/u/:user',element:<ProfilePage/>},
    {path:'/band/:band',element:<BandWikiPage/>},
    {path:'/band-add',element:<AddBand/>},
    {path:'/band-add/:band/members',element:<AddBandMembers/>},
    {path:'/artist/:artist',element:<ArtistWikiPage/>},
    {path:'/artist-add',element:<AddArtist/>},
    {path:'/album/:album',element:<AlbumWikiPage/>},
    {path:'/album-add',element:<AddAlbum/>},
    {path:'/album/:id/edit',element:<EditAlbum/>},
    {path:'/event/:event',element:<EventWikiPage/>},
    {path:'/event-add',element:<AddEvent/>},
    {path:'/search/:query',element:<SearchResultsPage/>},
    {path:'/settings',element:<UserSettings/>},
    {path:'*',element:<NotFound/>},
]
export default function App(){
    return (
        <BrowserRouter>
            <Routes>
                {routes.map(({path,element})=>(
                    <Route key={path} path={path} element={element}/>
                ))}
            </Routes>
        </BrowserRouter>
    )
}